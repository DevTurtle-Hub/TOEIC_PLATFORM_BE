package com.toeic.platform.modules.friendship.repository;

import com.toeic.platform.modules.friendship.entity.Friendship;
import com.toeic.platform.modules.friendship.enumeration.FriendshipStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    @EntityGraph(attributePaths = {"requester", "addressee"})
    Optional<Friendship> findByFriendshipId(Long friendshipId);

    @EntityGraph(attributePaths = {"requester", "addressee"})
    Optional<Friendship> findByUserOneIdAndUserTwoId(Integer userOneId, Integer userTwoId);

    @EntityGraph(attributePaths = {"requester", "addressee"})
    @Query("""
            select friendship
            from Friendship friendship
            where friendship.status = com.toeic.platform.modules.friendship.enumeration.FriendshipStatus.ACCEPTED
              and (friendship.userOneId = :userId or friendship.userTwoId = :userId)
            order by friendship.respondedAt desc, friendship.updatedAt desc
            """)
    Page<Friendship> findFriends(@Param("userId") Integer userId, Pageable pageable);

    @EntityGraph(attributePaths = {"requester", "addressee"})
    Page<Friendship> findByAddresseeUserIdAndStatusOrderByCreatedAtDesc(
            Integer addresseeUserId,
            FriendshipStatus status,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"requester", "addressee"})
    Page<Friendship> findByRequesterUserIdAndStatusOrderByCreatedAtDesc(
            Integer requesterUserId,
            FriendshipStatus status,
            Pageable pageable
    );
}
